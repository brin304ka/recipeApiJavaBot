package com.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class MyBot extends TelegramLongPollingBot {

    private final Map<Long, UserSession> sessions = new HashMap<>();
    private String language = "ru";

    @Override
    public String getBotUsername() {
        return "@recipesForMumbot";
    }

    @Override
    public String getBotToken() {
        return "7605976168:AAFs63sOkXcvMeHDrJWaNS3We7xp1pmQWyk";
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long id = update.getMessage().getChatId();
            String responce = null;
            Recipe recipe = new Recipe();
            UserSession session = sessions.get(id);

            try {
                if ((!(session == null)) && !session.isFinished) {
                    try {
                        ArrayList<Recipe> recipeList = new ArrayList<>();
                        switch (session.getSessionType()) {
                            case "titleSession":
                                String url = "https://www.themealdb.com/api/json/v1/1/search.php?s="
                                        + messageText.replace(" ", "_");
                                recipeList = recipe.getMultiplyRecipe(url);
                                ArrayList<String> recipeTitles = new ArrayList<>();
                                for (Recipe recipe2 : recipeList) {
                                    recipeTitles.add(recipe2.getTitle());
                                }
                                responce = "I found " + recipeList.size() + " results for " + messageText;
                                sendMessageWithButtons(id, responce, recipeTitles);
                                break;
                            case "categorySession":
                                ArrayList<String> recipeTitles2 = recipe.getRecipeTitles(
                                        "https://www.themealdb.com/api/json/v1/1/filter.php?c=" + messageText);
                                responce = "I found " + recipeTitles2.size() + " recipes in category " + messageText
                                        + ": \n";
                                sendMessageWithButtons(id, responce, recipeTitles2);

                                break;
                            default:
                                sendMessage(id, "Session type error");
                                break;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        sendMessage(id, "Nothing found for this request. Try another one");
                    }
                    session.endSession();
                    return;
                }

                switch (messageText) {
                    case "/start":
                        sendMessageWithKeyboard(id,
                                "Hi! I'm recipe bot. Let's choose what we are going to cook today!");
                        break;
                    case "Get random recipe":
                        responce = recipe.getRecipeText("https://www.themealdb.com/api/json/v1/1/random.php");
                        break;
                    case "Find recipe by title":
                        session = new UserSession("titleSession");
                        sessions.put(id, session);
                        sendMessage(id, "What recipe do you want to get?");
                        break;
                    case "Find recipe by category":
                        session = new UserSession("categorySession");
                        sessions.put(id, session);
                        sendMessage(id, "Recipes from which category do you want to get?");
                        break;
                    case "List all categories":
                        sendMessageWithButtons(id, "I found " + recipe.getCategories().size() + " categories\n ",
                        recipe.getCategories());
                        break;
                    case "Change recipe language":
                        ArrayList<String> languages = new ArrayList<>();
                        languages.add("English");
                        languages.add("Russian");
                        sendMessageWithButtons(id, "Choose language", languages);
                        break;
                    default:
                        responce = "I don't understand this command. Try something another";
                        break;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            try {
                sendMessage(id, responce);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (update.hasCallbackQuery()) {

            String callbackData = update.getCallbackQuery().getData();
            long chatId = update.getCallbackQuery().getMessage().getChatId();
            Recipe recipe = new Recipe();
            String responce = null;
            ArrayList<String> categories = new ArrayList<>();
            String queryType = "recipe";

            try {
                categories = recipe.getCategories();
            } catch (Exception e) {
                e.printStackTrace();
            }
            for (String category : categories) {
                if (category.equals(callbackData)) {
                    queryType = "category";
                }
            }

            if ("Russian".equals(callbackData) || "English".equals(callbackData)){
                queryType = "language";
            }

            if (queryType == "category") {
                ArrayList<String> recipeTitles = recipe.getRecipeTitles("https://www.themealdb.com/api/json/v1/1/filter.php?c=" + callbackData);
                try {
                    sendMessageWithButtons(chatId,"I found " + recipeTitles.size() + " recipes in category " + callbackData + ": \n",recipeTitles);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (queryType == "recipe") {
                try {
                    responce = recipe.getRecipeText(
                            "https://www.themealdb.com/api/json/v1/1/search.php?s=" + callbackData.replace(" ", "_"));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            try {
                sendMessage(chatId, responce);
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (queryType == "language") {
                switch (callbackData) {
                    case "Russian":
                        language = "ru";
                        try {
                            sendMessage(chatId, "Язык рецептов изменён на Русский");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case "English":
                        language = "en";
                        try {
                            sendMessage(chatId, "Recipe language changed to Englsih");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    default:

                        break;
                }
            }
        }
    }

    private void sendMessage(long id, String message) throws Exception {
        if(language == "ru"){
            Translate translate = new Translate();
            message = translate.translateLongText(message, "en", "ru");
        }
        int maxLength = 4096;

        if (message.length() > maxLength) {
            // Разделяем сообщение на части
            int start = 0;
            while (start < message.length()) {
                int end = Math.min(start + maxLength, message.length());
                String part = message.substring(start, end);
                // Отправляем каждую часть
                SendMessage sendMessage = new SendMessage();
                sendMessage.setChatId(id);
                sendMessage.setText(part);
                try {
                    execute(sendMessage);
                } catch (TelegramApiException e) {
                    e.printStackTrace();
                }
                start += maxLength;
            }
        } else {
            // Отправляем сообщение целиком
            SendMessage sendMessage = new SendMessage();
            sendMessage.setChatId(id);
            sendMessage.setText(message);
            try {
                execute(sendMessage);
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }
    }

    private void sendMessageWithKeyboard(long chatId, String text) throws Exception {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);

        ReplyKeyboardMarkup keyboardMarkup = new ReplyKeyboardMarkup();

        List<KeyboardRow> keyboard = new ArrayList<>();

        KeyboardRow row1 = new KeyboardRow();
        row1.add(new KeyboardButton("Get random recipe"));
        KeyboardRow row2 = new KeyboardRow();
        row2.add(new KeyboardButton("Find recipe by title"));
        row2.add(new KeyboardButton("Find recipe by category"));
        KeyboardRow row3 = new KeyboardRow();
        row3.add(new KeyboardButton("List all categories"));
        KeyboardRow row4 = new KeyboardRow();
        row4.add(new KeyboardButton("Change recipe language"));

        keyboard.add(row1);
        keyboard.add(row2);
        keyboard.add(row3);
        keyboard.add(row4);

        keyboardMarkup.setKeyboard(keyboard);

        keyboardMarkup.setOneTimeKeyboard(true);

        keyboardMarkup.setResizeKeyboard(false);

        message.setReplyMarkup(keyboardMarkup);

        try {
            execute(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendMessageWithButtons(long chatId, String text, ArrayList<String> titles) throws Exception {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);

        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();

        List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();

        for (String title : titles) {
            List<InlineKeyboardButton> rowInline = new ArrayList<>();
            InlineKeyboardButton button = new InlineKeyboardButton();
            button.setText(title);
            button.setCallbackData(title);
            rowInline.add(button);
            rowsInline.add(rowInline);
        }

        markupInline.setKeyboard(rowsInline);

        message.setReplyMarkup(markupInline);

        try {
            execute(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
