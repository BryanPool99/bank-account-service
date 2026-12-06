package com.bank.account.infrastructure.rest;

import com.bank.account.application.port.in.AccountUseCase;
import com.bank.account.infrastructure.rest.generated.api.AccountsApi;
import com.bank.account.infrastructure.rest.generated.model.AccountRequest;
import com.bank.account.infrastructure.rest.generated.model.AccountResponse;
import com.bank.account.infrastructure.rest.generated.model.AccountUpdateRequest;
import io.reactivex.rxjava3.core.Single;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adapts the generated account REST API to application use cases.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AccountController implements AccountsApi {

	private final AccountUseCase accountUseCase;

	private final AccountRestMapper mapper;

	/**
	 * Opens an account and returns the created resource.
	 *
	 * @param accountRequest account data from the request body
	 * @return created account with HTTP status 201
	 */
	@Override
	public Single<ResponseEntity<AccountResponse>> createAccount(AccountRequest accountRequest) {
		return Single.defer(() -> accountUseCase.create(mapper.toOpening(accountRequest)))
				.map(mapper::toResponse)
				.map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
	}

	/**
	 * Deletes the account identified by the path parameter.
	 *
	 * @param id account identifier
	 * @return empty response with HTTP status 204
	 */
	@Override
	public Single<ResponseEntity<Void>> deleteAccount(String id) {
		return accountUseCase.delete(id)
				.andThen(Single.fromCallable(() -> ResponseEntity.noContent().build()));
	}

	/**
	 * Retrieves an account by identifier.
	 *
	 * @param id account identifier
	 * @return account response with HTTP status 200
	 */
	@Override
	public Single<ResponseEntity<AccountResponse>> getAccountById(String id) {
		return accountUseCase.findById(id)
				.map(mapper::toResponse)
				.map(ResponseEntity::ok);
	}

	/**
	 * Retrieves accounts owned by a customer.
	 *
	 * @param customerId customer identifier
	 * @return customer account list with HTTP status 200
	 */
	@Override
	public Single<ResponseEntity<List<AccountResponse>>> getAccountsByCustomerId(String customerId) {
		return accountUseCase.findByCustomerId(customerId)
				.toList()
				.map(accounts -> accounts.stream().map(mapper::toResponse).toList())
				.map(ResponseEntity::ok);
	}

	/**
	 * Retrieves every account in the API response format.
	 *
	 * @return account list with HTTP status 200
	 */
	@Override
	public Single<ResponseEntity<List<AccountResponse>>> getAllAccounts() {
		return accountUseCase.findAll()
				.toList()
				.map(accounts -> accounts.stream().map(mapper::toResponse).toList())
				.map(ResponseEntity::ok);
	}

	/**
	 * Applies the supplied non-null fields to an account.
	 *
	 * @param id account identifier
	 * @param accountUpdateRequest requested changes
	 * @return updated account with HTTP status 200
	 */
	@Override
	public Single<ResponseEntity<AccountResponse>> patchAccount(String id, AccountUpdateRequest accountUpdateRequest) {
		return Single.defer(() -> accountUseCase.update(id, mapper.toUpdate(accountUpdateRequest)))
				.map(mapper::toResponse)
				.map(ResponseEntity::ok);
	}
}
