package com.example.laborator8;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Avion.class}, version = 1)
public abstract class AvionDatabase extends RoomDatabase {
    public abstract AvionDAO avionDAO();
}
