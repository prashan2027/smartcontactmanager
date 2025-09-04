package com.smartcontactmanager.helper;

public class helper 
{
	private String content;
	
	private String type;
	
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public helper() {
		super();
		// TODO Auto-generated constructor stub
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public helper(String content, String type) {
		super();
		this.content = content;
		this.type = type;
	}


}
