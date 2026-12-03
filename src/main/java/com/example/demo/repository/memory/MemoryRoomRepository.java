package com.example.demo.repository.memory;

import com.example.demo.model.Room;
import com.example.demo.repository.InMemoryRepository;
import com.example.demo.repository.RoomRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryRoomRepository extends InMemoryRepository<Room, String> implements RoomRepository {

    public MemoryRoomRepository() {
        super("r");
    }
}