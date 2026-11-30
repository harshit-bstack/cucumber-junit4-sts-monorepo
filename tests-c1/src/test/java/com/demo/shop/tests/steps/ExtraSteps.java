package com.demo.shop.tests.steps;

import com.demo.shop.catalog.Catalog;
import com.demo.shop.catalog.Product;
import com.demo.shop.returns.ReturnService;
import com.demo.shop.reviews.ReviewService;
import com.demo.shop.wishlist.Wishlist;
import cucumber.api.java.en.Given;
import cucumber.api.java.en.Then;
import cucumber.api.java.en.When;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Wishlist, returns and reviews steps. */
public class ExtraSteps {
    private final Catalog catalog = new Catalog();
    private final Wishlist wishlist = new Wishlist();
    private final ReturnService returns = new ReturnService();
    private final ReviewService reviews = new ReviewService();
    private ReturnService.Result returnResult;
    private Product deliveredProduct;
    private int deliveredQty;
    private int deliveredDaysAgo;
    private RuntimeException error;

    private Product product(String sku) {
        return catalog.findBySku(sku).orElseThrow(() -> new AssertionError("no product " + sku));
    }

    // --- wishlist ---
    @Given("^my wishlist is empty$")
    public void emptyWishlist() {
        assertEquals(0, wishlist.size());
    }

    @When("^I add \"([^\"]*)\" to my wishlist$")
    public void addWish(String sku) {
        wishlist.add(product(sku));
    }

    @When("^I remove \"([^\"]*)\" from my wishlist$")
    public void removeWish(String sku) {
        wishlist.remove(product(sku));
    }

    @Then("^my wishlist has (-?\\d+) items?$")
    public void wishCount(int count) {
        assertEquals(count, wishlist.size());
    }

    @Then("^my wishlist contains \"([^\"]*)\"$")
    public void wishContains(String sku) {
        assertTrue(wishlist.contains(product(sku)));
    }

    @Then("^my wishlist does not contain \"([^\"]*)\"$")
    public void wishNotContains(String sku) {
        assertFalse(wishlist.contains(product(sku)));
    }

    // --- returns ---
    @Given("^an order of (-?\\d+) x \"([^\"]*)\" was delivered (-?\\d+) days ago$")
    public void delivered(int qty, String sku, int days) {
        deliveredProduct = product(sku);
        deliveredQty = qty;
        deliveredDaysAgo = days;
    }

    @When("^I request a return$")
    public void requestReturn() {
        returnResult = returns.request(deliveredProduct, deliveredQty, deliveredDaysAgo);
    }

    @Then("^the return is \"([^\"]*)\"$")
    public void returnStatus(String status) {
        assertEquals(ReturnService.Status.valueOf(status), returnResult.getStatus());
    }

    @Then("^the refund is (-?\\d+) cents$")
    public void refund(long cents) {
        assertEquals(cents, returnResult.getRefundCents());
    }

    // --- reviews ---
    @When("^I review \"([^\"]*)\" with (-?\\d+) stars$")
    public void review(String sku, int stars) {
        try {
            reviews.review(sku, stars);
        } catch (RuntimeException e) {
            error = e;
        }
    }

    @Then("^\"([^\"]*)\" has (-?\\d+) reviews?$")
    public void reviewCount(String sku, int count) {
        assertEquals(count, reviews.count(sku));
    }

    @Then("^the average rating of \"([^\"]*)\" is (-?\\d+(?:\\.\\d+)?)$")
    public void average(String sku, double avg) {
        assertEquals(avg, reviews.average(sku), 0.001);
    }

    @Then("^the review is rejected$")
    public void reviewRejected() {
        assertNotNull(error);
    }
}
