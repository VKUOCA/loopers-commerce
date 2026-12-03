package com.loopers.infrastructure.user;

import com.loopers.domain.user.UserModel;
import com.loopers.domain.user.UserRepository;
import com.loopers.infrastructure.EntitySaver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@RequiredArgsConstructor
@Component
public class UserRepositoryImpl implements UserRepository {
    private final EntitySaver entitySaver;
    private final UserJpaRepository userJpaRepository;

    @Override
    public UserModel save(UserModel user) {
        return entitySaver.save(user);
    }

    @Override
    public Optional<UserModel> find(Long id) {
        return userJpaRepository.findById(id);
    }

    @Override
    public Optional<UserModel> findByEmail(String email) {
        return userJpaRepository.findByEmail(email);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }
}
