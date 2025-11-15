package com.stalstore.api.notifications;

import com.stalstore.api.users.UserEntity;
import com.stalstore.api.users.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository, UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
    }

    public List<SubscriptionEntity> list(long userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow();
        return subscriptionRepository.findByUser(user);
    }

    public SubscriptionEntity create(long userId, String type, String channel, Long itemId, Long lotId, BigDecimal priceThreshold) {
        UserEntity user = userRepository.findById(userId).orElseThrow();
        SubscriptionEntity s = new SubscriptionEntity();
        s.setUser(user);
        s.setType(type);
        s.setChannel(channel == null ? "INAPP" : channel);
        s.setItemId(itemId);
        s.setLotId(lotId);
        s.setPriceThreshold(priceThreshold);
        return subscriptionRepository.save(s);
    }

    public void delete(long id) {
        subscriptionRepository.deleteById(id);
    }
}









