package com.app.bank.extended.DTOs;

import lombok.Data;

@Data
public class DefaultResponse<T> {
    private String status; //"00" if sucess "99" if failed
    private String message; // "response message here
    private T data; //include data if we were getting something
}
