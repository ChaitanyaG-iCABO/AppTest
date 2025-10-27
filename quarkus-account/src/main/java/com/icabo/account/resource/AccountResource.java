package com.icabo.account.resource;

import com.icabo.account.dto.AccountCreateRequest;
import com.icabo.account.entity.Account;
import com.icabo.account.service.AccountService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/accounts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AccountResource {
    @Inject
    AccountService accountService;

    @POST
    @Transactional
    public Response createAccount(AccountCreateRequest request) {
        Account account = accountService.createAccount(request);
        return Response.ok(account).build();
    }

    @GET
    @Path("/{id}")
    public Response getAccount(@PathParam("id") long id) {
        Account account = accountService.getAccountById(id);
        if (account == null) {
            return Response.status(Response.Status.NOT_FOUND)
            .entity(JsonMessage.of("Account with id " + id + " not found"))
            .build();
        }
        return Response.ok(account).build();
    }
    // small helper class for simple JSON message responses
    public static class JsonMessage {
        public String message;
        public JsonMessage(String message) {
            this.message = message;
        }
        public static JsonMessage of(String msg) { return new JsonMessage(msg); }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
