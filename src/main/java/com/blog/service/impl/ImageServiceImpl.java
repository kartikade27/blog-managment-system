package com.blog.service.impl;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

@Service
public class ImageServiceImpl {

	private final Cloudinary cloudinary;

	public ImageServiceImpl(Cloudinary cloudinary) {
		super();
		this.cloudinary = cloudinary;
	}

	public Map<String, String> uploadImage(MultipartFile file, String folder) throws IOException {
	    @SuppressWarnings("unchecked")
		Map<String, Object> uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("folder", folder));

	    Map<String, String> response = new HashMap<>();
	    response.put("secure_url", uploadResult.get("secure_url").toString());
	    response.put("public_id", uploadResult.get("public_id").toString());

	    return response;
	}

	public void deleteImage(String publicId) throws IOException {
		this.cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
	}
}
