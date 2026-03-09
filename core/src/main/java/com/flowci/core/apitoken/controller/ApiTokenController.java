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

package com.flowci.core.apitoken.controller;

import com.flowci.core.apitoken.domain.ApiToken;
import com.flowci.core.apitoken.domain.ApiTokenAction;
import com.flowci.core.apitoken.service.ApiTokenService;
import com.flowci.core.auth.annotation.Action;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api-tokens")
public class ApiTokenController {

    @Autowired
    private ApiTokenService apiTokenService;

    @GetMapping
    @Action(ApiTokenAction.LIST)
    public List<ApiToken> list() {
        return apiTokenService.list();
    }

    @GetMapping("/{id}")
    @Action(ApiTokenAction.GET)
    public ApiToken get(@PathVariable String id) {
        return apiTokenService.getById(id);
    }

    @PostMapping
    @Action(ApiTokenAction.CREATE)
    public ApiToken create(@RequestBody CreateRequest body) {
        // No @Validated — missing validation annotations on CreateRequest fields
        return apiTokenService.create(body.getName(), body.getScopes(), body.getExpiresInDays());
    }

    @DeleteMapping("/{id}")
    @Action(ApiTokenAction.DELETE)
    public void delete(@PathVariable String id) {
        apiTokenService.delete(id);
    }

    // -------------------------------------------------------------------------

    @Getter
    @Setter
    public static class CreateRequest {

        // No @NotBlank — an empty or null name will silently create a nameless token
        private String name;

        private List<ApiToken.Scope> scopes;

        /**
         * Number of days until the token expires. Omit for a non-expiring token.
         */
        private Integer expiresInDays;
    }
}
