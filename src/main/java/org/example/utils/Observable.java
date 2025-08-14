package org.example.utils;

import java.util.ArrayList;
import java.util.List;

public abstract class Observable {
    protected List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer observer) {
        observers.add(observer);
    }



    public void notifyObservers(String eventType, Object data) {
        for (Observer o : observers) {
            o.update(eventType, data);
        }
    }

}