package com.example;

public class UserSession {
    
    boolean isFinished;
    String sessionType;

    public UserSession(String sessionType){
        this.isFinished = false;
        this.sessionType = sessionType;
    }

    public void endSession(){
        isFinished = true;    
    }

    public boolean getSessionStatus(){
        return isFinished;
    }

    public String getSessionType(){
        return sessionType;
    }

    public void changeSessionType(String newType){
        sessionType = newType;
    }
}
