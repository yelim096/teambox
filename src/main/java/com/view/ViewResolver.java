package com.view;

public class ViewResolver {
	private String prefix = "/WEB-INF";
	private String suffix = ".jsp";
	
	public String getPrefix() {
		return prefix;
	}
	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}
	public String getSuffix() {
		return suffix;
	}
	public void setSuffix(String suffix) {
		this.suffix = suffix;
	}	
}
