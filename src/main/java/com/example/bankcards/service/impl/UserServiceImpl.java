package com.example.bankcards.service.impl;

import com.example.bankcards.dto.requestDto.ChangePasswordRequestDTO;
import com.example.bankcards.dto.responseDto.CardBalanceResponseDTO;
import com.example.bankcards.dto.requestDto.UserUpdateRequestDTO;
import com.example.bankcards.dto.requestDto.UserRequestDTO;
import com.example.bankcards.dto.responseDto.CardResponseDTO;
import com.example.bankcards.dto.responseDto.JwtAuthenticationResponseDTO;
import com.example.bankcards.dto.responseDto.UserResponseDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UserAlreadyExistsException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtService;
import com.example.bankcards.service.IUserService;
import com.example.bankcards.util.MaskCardsNumber;
import jakarta.validation.ValidationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements IUserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final CardRepository cardRepository;
    private final CardMapper cardMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserServiceImpl(UserMapper userMapper, UserRepository userRepository,
                           CardRepository cardRepository, CardMapper cardMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {

        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.cardRepository = cardRepository;
        this.cardMapper = cardMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public User registerUser(UserRequestDTO requestDTO) {

        if (userRepository.existsByUsername(requestDTO.getUsername())) {
            throw new UserAlreadyExistsException("Пользователь с таким логином уже существует");
        }
        User user = userMapper.toUserEntity(requestDTO);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Идентификатор пользователя должен быть положительным числом");
        }

        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("Пользователь с ID = %d не найден", id)
                ));
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(userMapper::toUserResponseDTO);
    }


    @Transactional
    public UserResponseDTO updateUser(Long id, UserUpdateRequestDTO dto) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Идентификатор пользователя должен быть положительным числом");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("Пользователь с ID = %d не найден", id)
                ));

        if (dto.getUsername() != null) user.setUsername(dto.getUsername());
        if (dto.getFirstName() != null) user.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) user.setLastName(dto.getLastName());
        if (dto.getMiddleName() != null) user.setMiddleName(dto.getMiddleName());
        if (dto.getPhoneNumber() != null) user.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getBirthday() != null) user.setBirthday(dto.getBirthday());

        return userMapper.toUserResponseDTO(user);

    }

    @Transactional
    public void deleteUser(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Идентификатор пользователя должен быть положительным числом");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("Пользователь с ID = %d не найден", id)
                ));

        userRepository.delete(user);
    }

    @Transactional
    public void activateUser(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Идентификатор пользователя должен быть положительным числом");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("Пользователь с ID = %d не найден", id)
                ));

        user.setEnabled(true);
    }

    @Transactional
    public void deactivateUser(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Идентификатор пользователя должен быть положительным числом");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("Пользователь с ID = %d не найден", id)
                ));

        user.setEnabled(false);
    }

    @Transactional(readOnly = true)
    public List<CardResponseDTO> getAllCardsUser(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Идентификатор пользователя должен быть положительным числом");
        }

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("Пользователь с id " + userId + " не найден");
        }
        List<Card> cards = cardRepository.findAllByOwnerId(userId);
        if (cards.isEmpty()) {
            throw new CardNotFoundException("У пользователя нет карт");
        }

        return cards.stream()
                .map(cardMapper::toCardResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CardBalanceResponseDTO> getUserBalances(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("Пользователь с id " + userId + " не найден");
        }
        List<Card> cards = cardRepository.findAllByOwnerId(userId);

        if (cards.isEmpty()) {
            throw new CardNotFoundException("У пользователя нет карт");
        }

        return cards.stream()
                .map(card -> new CardBalanceResponseDTO(MaskCardsNumber.MaskCardNumber(card.getCardNumber()), card.getBalance()))
                .toList();
    }

    @Transactional(readOnly = true)
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    @Override
    public void changeAdminPassword(ChangePasswordRequestDTO dto, Long userId) {

        User admin = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        // Проверяем текущий пароль
        if (!passwordEncoder.matches(dto.getCurrentPassword(), admin.getPassword())) {
            throw new ValidationException("Текущий пароль указан неверно");
        }

        // Проверяем совпадение нового и подтверждения
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new ValidationException("Новый пароль и подтверждение не совпадают");
        }

        // Проверяем, что новый пароль не совпадает со старым
        if (dto.getNewPassword().equals(dto.getCurrentPassword())) {
            throw new ValidationException("Новый пароль должен отличаться от текущего");
        }

        admin.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(admin);
    }


}
