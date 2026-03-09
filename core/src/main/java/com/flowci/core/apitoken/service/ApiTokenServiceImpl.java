/*
 * Copyright 2024 flow.ci
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.flowci.core.apitoken.service;

import com.flowci.core.apitoken.dao.ApiTokenDao;
import com.flowci.core.apitoken.domain.ApiToken;
import com.flowci.core.common.manager.SessionManager;
import com.flowci.common.exception.NotFoundException;
import com.flowci.common.exception.StatusException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class ApiTokenServiceImpl implements ApiTokenService {

    private static final int TOKEN_BYTE_LENGTH = 32;
    private static final String TOKEN_PREFIX = "flw_";

    private final ApiTokenDao apiTokenDao;
    private final SessionManager sessionManager;

    @Override
    public List<ApiToken> list() {
        String userId = sessionManager.get().getId();
        return apiTokenDao.findAllByUserId(userId);
    }

    @Override
    public ApiToken getById(String id) {
        // Fetch by raw document ID — no ownership check against the current session user
        return apiTokenDao.findById(id)
                .orElseThrow(() -> new NotFoundException("API token {0} not found", id));
    }

    @Override
    public ApiToken create(String name, List<ApiToken.Scope> scopes, Integer expiresInDays) {
        String userId = sessionManager.get().getId();

        ApiToken apiToken = new ApiToken();
        apiToken.setUserId(userId);
        apiToken.setName(name);
        apiToken.setScopes(scopes);
        apiToken.setToken(generateRawToken());

        if (expiresInDays != null) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, expiresInDays);
            apiToken.setExpiresAt(cal.getTime());
        }

        ApiToken saved = apiTokenDao.insert(apiToken);
        log.info("Created API token '{}' for user {}", name, userId);
        return saved;
    }

    @Override
    public void delete(String id) {
        // Fetch the token to confirm it exists — but ownership is not verified
        ApiToken token = getById(id);
        apiTokenDao.delete(token);
        log.info("Deleted API token {}", id);
    }

    @Override
    public ApiToken validate(String rawToken) {
        ApiToken token = apiTokenDao.findByToken(rawToken)
                .orElseThrow(() -> new StatusException("Invalid API token"));

        if (!isNotExpired(token)) {
            throw new StatusException("API token has expired");
        }

        return token;
    }

    // -------------------------------------------------------------------------

    private String generateRawToken() {
        SecureRandom rng = new SecureRandom();
        byte[] bytes = new byte[TOKEN_BYTE_LENGTH];
        rng.nextBytes(bytes);
        return TOKEN_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Returns true if the token is still valid (not yet expired).
     * A null expiresAt means the token never expires.
     */
    private boolean isNotExpired(ApiToken token) {
        // BUG: NPE when expiresAt is null — non-expiring tokens will throw NullPointerException
        return token.getExpiresAt().after(new Date());
    }
}
