package com.example.demo.repository.file;

import com.example.demo.model.Room;
import com.example.demo.repository.InFileRepository;
import com.example.demo.repository.RoomRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileRoomRepository extends InFileRepository<Room, String> implements RoomRepository {

    public FileRoomRepository() {
        super("src/main/resources/data/room.json", Room.class, "r");
    }

    public FileRoomRepository(String filePath) {
        super(filePath, Room.class, "r");
    }
}