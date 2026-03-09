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

package com.flowci.core.apitoken.domain;

import com.flowci.core.common.domain.Mongoable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Personal API token for programmatic access to flow.ci API.
 * Tokens are scoped and can optionally expire.
 */
@Document(collection = "api_token")
@Getter
@Setter
@NoArgsConstructor
public class ApiToken extends Mongoable {

    public enum Scope {
        READ,
        WRITE,
        ADMIN
    }

    /**
     * ID of the user who owns this token
     */
    @Indexed(name = "index_api_token_user_id")
    private String userId;

    /**
     * Human-readable label for the token, e.g. "CI pipeline - staging"
     */
    private String name;

    /**
     * The raw token value presented to the user on creation.
     * Stored as-is for now to support fast lookup.
     */
    @Indexed(unique = true, name = "index_api_token_value")
    private String token;

    private List<Scope> scopes = new ArrayList<>();

    /**
     * Null means the token never expires.
     */
    private Date expiresAt;
}
