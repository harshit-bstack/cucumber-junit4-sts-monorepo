package com.demo.shop.tests.steps;

import com.demo.shop.auth.AuthService;
import com.demo.shop.auth.AuthService.LoginResult;
import cucumber.api.java.en.Given;
import cucumber.api.java.en.Then;
import cucumber.api.java.en.When;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AuthSteps {
    private final AuthService auth = new AuthService();
    private LoginResult lastResult;

    @Given("^the user \"([^\"]*)\" is logged in$")
    public void loggedIn(String user) {
        assertEquals(LoginResult.SUCCESS, auth.login(user, "testingisfun99"));
    }

    @When("^\"([^\"]*)\" logs in with password \"([^\"]*)\"$")
    public void login(String user, String password) {
        lastResult = auth.login(user, password);
    }

    @When("^\"([^\"]*)\" fails to log in (-?\\d+) times$")
    public void failLogins(String user, int times) {
        for (int i = 0; i < times; i++) lastResult = auth.login(user, "wrong-password");
    }

    @When("^\"([^\"]*)\" logs out$")
    public void logout(String user) {
        auth.logout(user);
    }

    @Then("^the login result is \"([^\"]*)\"$")
    public void loginResult(String expected) {
        assertEquals(LoginResult.valueOf(expected), lastResult);
    }

    @Then("^\"([^\"]*)\" has an active session$")
    public void hasSession(String user) {
        assertTrue(auth.isLoggedIn(user));
    }

    @Then("^\"([^\"]*)\" has no active session$")
    public void noSession(String user) {
        assertFalse(auth.isLoggedIn(user));
    }
}
