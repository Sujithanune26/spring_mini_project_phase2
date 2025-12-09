package com.bankingsystem.transaction.client;

import com.bankingsystem.transaction.dto.AccountDto;
import com.bankingsystem.transaction.dto.BalanceUpdateRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "account-service")
public interface AccountClient {

    Logger log = LoggerFactory.getLogger(AccountClient.class);

    // ---------- GET ACCOUNT ----------
    @GetMapping("/api/accounts/{accNo}")
    default AccountDto getAccount(@PathVariable("accNo") String accNo) {
        log.info("➡ Feign GET AccountService.getAccount accNo={}", accNo);
        return getAccountFeign(accNo);
    }

    @GetMapping("/api/accounts/{accNo}")
    AccountDto getAccountFeign(@PathVariable("accNo") String accNo);

    // ---------- UPDATE BALANCE ----------
    @PutMapping("/api/accounts/{accNo}/balance")
    default AccountDto updateBalance(@PathVariable("accNo") String accNo,
                                     @RequestBody BalanceUpdateRequest req) {

        log.info("➡ Feign PUT AccountService.updateBalance accNo={} amount={}",
                 accNo, req.getAmount());

        return updateBalanceFeign(accNo, req);
    }

    @PutMapping("/api/accounts/{accNo}/balance")
    AccountDto updateBalanceFeign(@PathVariable("accNo") String accNo,
                                  @RequestBody BalanceUpdateRequest req);
}

