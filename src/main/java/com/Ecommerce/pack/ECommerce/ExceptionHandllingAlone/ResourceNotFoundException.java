package com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone;

public class ResourceNotFoundException  extends RuntimeException{
    String resourseName;
    String field;
    String fieldName;
    Long fieldId;
    public ResourceNotFoundException(String resourseName, String field, String fieldName)
    {
        super(String.format("%s not found with %s : %s",resourseName,field,fieldName));
        this.resourseName = resourseName;
        this.field = field;
        this.fieldName = fieldName;
    }

    public ResourceNotFoundException(String resourseName, String field, long fieldId)
    {
        super(String.format("%s not found with %s : %d",resourseName,field,fieldId));
        this.resourseName = resourseName;
        this.field = field;
        this.fieldName = fieldName;
    }
    public ResourceNotFoundException()
    {

    }
}
