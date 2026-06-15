package com.avimax.central.service;

import com.avimax.central.entity.User;
import com.avimax.central.entity.UserGalponAccess;
import com.avimax.central.repository.UserGalponAccessRepository;
import com.avimax.central.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final UserGalponAccessRepository accessRepository;

    public UserService(UserRepository userRepository, UserGalponAccessRepository accessRepository) {
        this.userRepository = userRepository;
        this.accessRepository = accessRepository;
    }

    public User create(User user) {
        user.setCreatedAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());
        user.setActive(user.getActive() == null || user.getActive());
        return userRepository.save(user);
    }

    public List<User> list() { return userRepository.findAll(); }

    public UserGalponAccess grantAccess(Long userId, Long galponId, String permissionLevel) {
        UserGalponAccess access = UserGalponAccess.builder()
                .userId(userId)
                .galponId(galponId)
                .permissionLevel(permissionLevel)
                .createdAt(OffsetDateTime.now())
                .build();
        return accessRepository.save(access);
    }

    public List<UserGalponAccess> listAccess(Long userId) { return accessRepository.findByUserId(userId); }
}
