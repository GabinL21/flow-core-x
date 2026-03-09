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

import com.flowci.core.apitoken.domain.ApiToken;

import java.util.List;

public interface ApiTokenService {

    /**
     * List all API tokens belonging to the current user.
     */
    List<ApiToken> list();

    /**
     * Get a single API token by its document ID.
     */
    ApiToken getById(String id);

    /**
     * Create a new API token for the current user.
     *
     * @param name        human-readable label
     * @param scopes      list of requested scopes
     * @param expiresInDays days until expiry, null for no expiration
     * @return the created token (including the raw token value)
     */
    ApiToken create(String name, List<ApiToken.Scope> scopes, Integer expiresInDays);

    /**
     * Revoke (delete) an API token by its document ID.
     */
    void delete(String id);

    /**
     * Validate a raw token string and return the associated token record
     * if it exists and has not expired.
     */
    ApiToken validate(String rawToken);
}
