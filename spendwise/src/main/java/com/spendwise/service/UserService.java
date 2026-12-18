package com.spendwise.service;

import org.springframework.stereotype.Service;

import com.spendwise.dto.UpdateCurPreferenceRequest;
import com.spendwise.dto.UserCurPreferenceResponse;
import com.spendwise.exception.customException.CurrencyNotAvailable;
import com.spendwise.exception.customException.UserNotFoundException;
import com.spendwise.model.Currency;
import com.spendwise.repository.CurrencyRepository;
import com.spendwise.repository.UserRepository;

@Service
public class UserService {
    final CurrencyRepository currencyRepos;
    final UserRepository userRepository;

    public UserService(CurrencyRepository currencyRepos, UserRepository userRepository) {
        this.currencyRepos = currencyRepos;
        this.userRepository = userRepository;
    }

    public UserCurPreferenceResponse getCurrForUser(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);
        var currency = user.getCurrency();
        return new UserCurPreferenceResponse(
                currency.getCurrencyId(),
                currency.getCurrencyCode(),
                currency.getSymbol());
    }

    public UserCurPreferenceResponse setCurrForUser(UpdateCurPreferenceRequest request) {
        Currency cur=currencyRepos.findById(request.currencyId())
        .orElseThrow(()->new CurrencyNotAvailable());
        return new UserCurPreferenceResponse(
            cur.getCurrencyId(),
            cur.getCurrencyCode(),
            cur.getSymbol()
        );
    }
}
