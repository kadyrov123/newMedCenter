package kg.demo.newmedcenter.service;

import kg.demo.newmedcenter.dto.PasswordChangeDto;
import kg.demo.newmedcenter.dto.UserDto;
import kg.demo.newmedcenter.entity.User;
import kg.demo.newmedcenter.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    @Transactional(readOnly = true)
    public List<User> getAllDoctors() {
        return userRepository.findByRole(User.Role.DOCTOR);
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    String message = messageSource.getMessage("error.user.not.found.id",
                        new Object[]{id}, LocaleContextHolder.getLocale());
                    return new RuntimeException(message);
                });
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    String message = messageSource.getMessage("error.user.not.found.username",
                        new Object[]{username}, LocaleContextHolder.getLocale());
                    return new RuntimeException(message);
                });
    }

    @Transactional
    public User createUser(UserDto userDto) {
        if (userRepository.existsByUsername(userDto.getUsername())) {
            String message = messageSource.getMessage("error.username.exists", null, LocaleContextHolder.getLocale());
            throw new RuntimeException(message);
        }

        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setFullName(userDto.getFullName());
        user.setRole(userDto.getRole());
        user.setEnabled(userDto.getEnabled() != null ? userDto.getEnabled() : true);

        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Long id, UserDto userDto) {
        User user = findById(id);

        if (!user.getUsername().equals(userDto.getUsername()) &&
                userRepository.existsByUsername(userDto.getUsername())) {
            String message = messageSource.getMessage("error.username.exists", null, LocaleContextHolder.getLocale());
            throw new RuntimeException(message);
        }

        user.setUsername(userDto.getUsername());
        user.setFullName(userDto.getFullName());
        user.setRole(userDto.getRole());
        user.setEnabled(userDto.getEnabled() != null ? userDto.getEnabled() : true);

        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }

        return userRepository.save(user);
    }

    @Transactional
    public void toggleUserStatus(Long id) {
        User user = findById(id);
        user.setEnabled(!user.getEnabled());
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(String username, PasswordChangeDto passwordChangeDto) {
        User user = findByUsername(username);

        if (!passwordEncoder.matches(passwordChangeDto.getCurrentPassword(), user.getPassword())) {
            String message = messageSource.getMessage("error.password.incorrect", null, LocaleContextHolder.getLocale());
            throw new RuntimeException(message);
        }

        if (!passwordChangeDto.getNewPassword().equals(passwordChangeDto.getConfirmPassword())) {
            String message = messageSource.getMessage("error.password.mismatch", null, LocaleContextHolder.getLocale());
            throw new RuntimeException(message);
        }

        user.setPassword(passwordEncoder.encode(passwordChangeDto.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setRole(user.getRole());
        dto.setEnabled(user.getEnabled());
        return dto;
    }
}
