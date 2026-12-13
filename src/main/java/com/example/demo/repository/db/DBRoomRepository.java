package com.example.demo.repository.db;

import com.example.demo.model.Room;
import com.example.demo.repository.DBRepository;
import com.example.demo.repository.RoomRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("mysql")
public class DBRoomRepository extends DBRepository<Room, String> implements RoomRepository {

    public DBRoomRepository(TransactionTemplate transactionTemplate) {
        super(transactionTemplate, Room.class, "r");
    }
}