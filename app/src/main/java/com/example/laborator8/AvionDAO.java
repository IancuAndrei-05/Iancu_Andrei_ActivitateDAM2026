package com.example.laborator8;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AvionDAO {
//pentru inceput instert si query
    @Insert
    void insertAvion(Avion avion);

    @Query("SELECT * FROM Avioane")
    List<Avion> getAllAvioane();

    @Query("SELECT * FROM Avioane WHERE model = :model LIMIT 1")
    Avion getAvionDupaModel(String model);


}
//ce facem azi nu intra - stocare persisenta
//baze de date si retele intra