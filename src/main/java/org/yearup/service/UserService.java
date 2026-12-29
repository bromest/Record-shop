package org.yearup.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.Order;
import org.yearup.models.User;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.ProfileRepository;
import org.yearup.repository.ShoppingCartRepository;
import org.yearup.repository.UserRepository;

import java.util.List;

@Service
public class UserService
{
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final ShoppingCartRepository shoppingCartRepository;
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;

    public UserService(UserRepository userRepository,
                       ProfileRepository profileRepository,
                       ShoppingCartRepository shoppingCartRepository,
                       OrderRepository orderRepository,
                       OrderLineItemRepository orderLineItemRepository)
    {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.shoppingCartRepository = shoppingCartRepository;
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
    }

    public List<User> getAll()
    {
        return userRepository.findAll();
    }

    public User getUserById(int userId)
    {
        return userRepository.findById(userId).orElse(null);
    }

    public User getByUserName(String username)
    {
        return userRepository.findByUsername(username);
    }

    public int getIdByUsername(String username)
    {
        User user = userRepository.findByUsername(username);
        return user != null ? user.getId() : -1;
    }

    public boolean exists(String username)
    {
        return userRepository.existsByUsername(username);
    }

    public User create(User user)
    {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // Delete the entire user account and all related data in foreign-key order
    @Transactional
    public void deleteAccount(int userId)
    {
        List<Order> orders = orderRepository.findByUserId(userId);
        for (Order order : orders)
        {
            orderLineItemRepository.deleteByOrderId(order.getOrderId());
        }
        orderRepository.deleteByUserId(userId);
        shoppingCartRepository.deleteByUserId(userId);
        if (profileRepository.existsById(userId))
        {
            profileRepository.deleteById(userId);
        }
        userRepository.deleteById(userId);
    }
}
