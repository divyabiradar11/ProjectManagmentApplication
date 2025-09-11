package com.projectmanagement.service;

import com.projectmanagement.Modal.PlanType;
import com.projectmanagement.Modal.Subscription;
import com.projectmanagement.Modal.User;

public interface SubscriptionService {

    Subscription createSubscription(User user);

    Subscription getUsersSubscription(long userId)throws Exception;

    Subscription upgradeSubscription(Long userId, PlanType planType);

    boolean isvalid(Subscription subscription);
}
