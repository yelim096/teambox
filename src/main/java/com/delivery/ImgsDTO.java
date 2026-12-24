package com.delivery;

public class ImgsDTO {
	private int file_id;
	private String original_img;
	private String file_path;
	private String created_at;
	public int getFile_id() {
		return file_id;
	}
	public void setFile_id(int file_id) {
		this.file_id = file_id;
	}
	public String getOriginal_img() {
		return original_img;
	}
	public void setOriginal_img(String original_img) {
		this.original_img = original_img;
	}
	public String getFile_path() {
		return file_path;
	}
	public void setFile_path(String file_path) {
		this.file_path = file_path;
	}
	public String getCreated_at() {
		return created_at;
	}
	public void setCreated_at(String created_at) {
		this.created_at = created_at;
	}
	@Override
	public String toString() {
		return "ImgsDTO [file_id=" + file_id + ", original_img=" + original_img + ", file_path=" + file_path
				+ ", created_at=" + created_at + "]";
	}
	
	
}