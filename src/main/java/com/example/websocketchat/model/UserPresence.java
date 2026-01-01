package com.example.websocketchat.model;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPresence {
    
    private String username;
    private String status; // ONLINE, OFFLINE, TYPING
    private String roomId;
    private Long lastActive;
}
