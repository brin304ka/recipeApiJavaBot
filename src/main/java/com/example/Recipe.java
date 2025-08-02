package com.example;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Recipe {
    String title;
    String category;
    String instruction;
    String ingredients;
    String photoURL;

    public String getRecipeText(String url) throws Exception{
        ApiController apiController = new ApiController();
        JSONObject object = apiController.getJSON(url);

        title = object.getString("strMeal");
        category = object.getString("strCategory");

        String ingredients2 ="";
        int a = 1;
        boolean status = true;
        while(status){
            ingredients2 = ingredients2 + (object.getString("strIngredient" + a) + ": " +  object.getString("strMeasure" + a) + "\n");
            a++;
            if(a>20){
                break;
            }
            try {
                status = !(object.getString("strIngredient" + a) == null) && !(object.getString("strIngredient" + a).equalsIgnoreCase(""));
            } catch (JSONException e) {
                status =false;
            }
            
        }
        ingredients  = ingredients2;
        
        instruction = object.getString("strInstructions");

        try {
            photoURL = object.getString("strMealThumb");
        } catch (Exception e) {
            System.out.println(title);
        }
        
        return title + "\n \n" + "Category: " + category + "\n \n" + ingredients + "\n \n" + instruction;
    }

    public ArrayList<Recipe> getMultiplyRecipe(String url1) throws Exception{
        ArrayList<Recipe> recipeList = new ArrayList<>();
        try {
            URL url = new URL(url1);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder responseContent = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    responseContent.append(inputLine);
                }
                in.close();

                JSONObject jsonObject = new JSONObject(responseContent.toString());

                JSONArray mealsArray = jsonObject.optJSONArray("meals");

                if (mealsArray != null) {
                    for (int i = 0; i < mealsArray.length(); i++) {
                        try {
                            JSONObject object = mealsArray.getJSONObject(i);
                            Recipe recipe = new Recipe();
                            recipe.setTitle(object.getString("strMeal"));
                            recipe.setCategory(object.getString("strCategory"));

                            String ingredients ="";
                            int a = 1;
                            boolean status = false;
                            while(status){
                                ingredients = ingredients + (object.getString("strIngredient" + a) + ": " +  object.getString("strMeasure" + a) + "\n");
                                a++;
                                if(a>20){
                                    break;
                                }
                                try {
                                    status = !(object.getString("strIngredient" + a) == null) && !(object.getString("strIngredient" + a).equalsIgnoreCase(""));
                                } catch (JSONException e) {
                                    status = false;
                                }
                            }
                            recipe.setIngredients(ingredients);
        
                            recipe.setInstruction(object.getString("strInstructions"));

                            recipe.setPhotoURL(object.getString("strMealThumb"));
                            recipeList.add(recipe);
                        } catch (JSONException e) {

                        }
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return recipeList;
    }

    public ArrayList<String> getRecipeTitles(String url1){
        ArrayList<String> recipeTitles = new ArrayList<>();
        try {
            URL url = new URL(url1);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder responseContent = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    responseContent.append(inputLine);
                }
                in.close();

                JSONObject jsonObject = new JSONObject(responseContent.toString());

                JSONArray mealsArray = jsonObject.optJSONArray("meals");

                if (mealsArray != null) {
                    for (int i = 0; i < mealsArray.length(); i++) {
                        JSONObject object = mealsArray.getJSONObject(i);
                        String recipeTitle = object.getString("strMeal");
                        recipeTitles.add(recipeTitle);
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return recipeTitles;
    }

    public ArrayList<String> getCategories() throws Exception{
        ArrayList<String> categories = new ArrayList<>();
        try {
            URL url = new URL("https://www.themealdb.com/api/json/v1/1/list.php?c=list");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");


            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder responseContent = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    responseContent.append(inputLine);
                }
                in.close();


                JSONObject jsonObject = new JSONObject(responseContent.toString());

                JSONArray mealsArray = jsonObject.optJSONArray("meals");

                if (mealsArray != null) {
                    for (int i = 0; i < mealsArray.length(); i++) {
                        JSONObject object = mealsArray.getJSONObject(i);
                        String category = object.getString("strCategory");
                        categories.add(category);
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return categories;
    }
}
