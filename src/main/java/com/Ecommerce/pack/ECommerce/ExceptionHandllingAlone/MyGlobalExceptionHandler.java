package com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone;

import com.Ecommerce.pack.ECommerce.Payload.APIResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class MyGlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class) // exist exception
    public ResponseEntity<Map<String, String>> myMethodArgumentNotValidException(MethodArgumentNotValidException e)
    {
        Map<String, String> response = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(error ->
        {
            String feildName = ((FieldError)error).getField();
            String message = error.getDefaultMessage();
            response.put(feildName,message);
        });
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

 /*  @ExceptionHandler(ResourceNotFoundException.class) // user exception
    public ResponseEntity<String> myResourceNotFoundException(ResourceNotFoundException e)
    {
      String message = e.getMessage();
      return new ResponseEntity<>(message,HttpStatus.NOT_FOUND);
    }*/

    @ExceptionHandler(ResourceNotFoundException.class) // user exception
    public ResponseEntity<APIResponse> myResourceNotFoundException(ResourceNotFoundException e)
    {
        String message = e.getMessage();
        APIResponse obj = new APIResponse(message,false);
        return new ResponseEntity<>(obj,HttpStatus.NOT_FOUND);
    }

   /* @ExceptionHandler(APIException.class)
    public ResponseEntity<String> myAPIException(APIException e)
    {
        String message = e.getMessage();
        return new ResponseEntity<>(message,HttpStatus.BAD_REQUEST);
    }*/ // here just send response as string

    // here send response with some common format, that is given
    // by APIResponse
    // There is no relation between APIresponse and APIException
    @ExceptionHandler(APIException.class)
    public ResponseEntity<APIResponse> myAPIException(APIException e)
    {
        String message = e.getMessage();
        APIResponse obj = new APIResponse(message,false);
        return new ResponseEntity<>(obj,HttpStatus.BAD_REQUEST);
    }
}
