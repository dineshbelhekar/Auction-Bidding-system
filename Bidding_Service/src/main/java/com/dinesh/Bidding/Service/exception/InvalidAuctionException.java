package com.dinesh.Bidding.Service.exception;

public class InvalidAuctionException extends RuntimeException{

    public InvalidAuctionException(String message){
        super(message);
    }
}
