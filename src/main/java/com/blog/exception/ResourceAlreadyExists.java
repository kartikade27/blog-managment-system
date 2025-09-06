package com.blog.exception;

@SuppressWarnings("serial")
public class ResourceAlreadyExists extends RuntimeException {

	public ResourceAlreadyExists(String message) {
		super(message);
	}

	
}
