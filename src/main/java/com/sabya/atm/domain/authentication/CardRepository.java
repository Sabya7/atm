package com.sabya.atm.domain.authentication;

import java.util.Optional;


public interface CardRepository {

    void save(Card card);


    Optional<Card> findById(String cardId);


    Optional<Card> findByCardNumber(String cardNumber);


    boolean existsByCardNumber(String cardNumber);

    void delete(String cardId);
}
