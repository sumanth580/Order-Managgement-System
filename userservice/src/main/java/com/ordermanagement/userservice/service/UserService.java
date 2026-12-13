package com.ordermanagement.userservice.service;

import com.ordermanagement.userservice.dto.UserRequest;
import com.ordermanagement.userservice.dto.UserResponse;
import com.ordermanagement.userservice.entity.User;
import com.ordermanagement.userservice.expection.DuplicateEmailException;
import com.ordermanagement.userservice.expection.UserNotFoundException;
import com.ordermanagement.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional (readOnly=true)
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse createUser(UserRequest request){
        String email = normalizeEmail(request.email());

        if(userRepository.existsByEmail(email)){
            throw new DuplicateEmailException("Email already exists");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPhone(request.phone());

        User savedUser = userRepository.save(user);

        return MapUserToResponse(savedUser);
    }



//get all users
    public List<UserResponse> getAllUsers(){
        return userRepository.findAll()
                .stream()
                .map(this::MapUserToResponse)
                .toList();
    }

//get all users By id
    public UserResponse getUserById(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User does not exits"+ id));
        return MapUserToResponse(user);
    }



//Update user

    @Transactional
    public UserResponse updateUser(Long id, UserRequest request){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User does not exits"+ id));

        String email = normalizeEmail(request.email());

        if(userRepository.existsByEmailAndIdNot(email,id)){
            throw new DuplicateEmailException("Email already used by another user"+ email);
        }

        user.setName(request.name().trim());
        user.setPhone(request.phone());
        user.setEmail(email);

        User UpdatedUser = userRepository.save(user);
        return MapUserToResponse(UpdatedUser);
    }

//delete users by id

    @Transactional
    public void deleteUser(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new UserNotFoundException("User does not exits with:"+ id));

        userRepository.delete(user);
    }

    private UserResponse MapUserToResponse(User savedUser) {
            return new UserResponse(
                    savedUser.getId(),
                    savedUser.getName(),
                    savedUser.getEmail(),
                    savedUser.getPhone()
            );
    }

    private String normalizeEmail(String email){
        if(email == null){
            throw new IllegalArgumentException("Email cannot be null");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
