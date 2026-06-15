package com.avimax.central.controller;

import com.avimax.central.entity.User;
import com.avimax.central.entity.UserGalponAccess;
import com.avimax.central.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<User> create(@RequestBody User user) { return ResponseEntity.ok(service.create(user)); }

    @GetMapping
    public ResponseEntity<List<User>> list() { return ResponseEntity.ok(service.list()); }

    @PostMapping("/{userId}/galpones/{galponId}/access")
    public ResponseEntity<UserGalponAccess> grant(@PathVariable Long userId, @PathVariable Long galponId, @RequestParam String permissionLevel) {
        return ResponseEntity.ok(service.grantAccess(userId, galponId, permissionLevel));
    }

    @GetMapping("/{userId}/galpones")
    public ResponseEntity<List<UserGalponAccess>> access(@PathVariable Long userId) { return ResponseEntity.ok(service.listAccess(userId)); }
}
