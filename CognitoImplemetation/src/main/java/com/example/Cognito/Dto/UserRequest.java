/**
 * 
 */
package com.example.Cognito.Dto;

public class UserRequest {

	public UserRequest(String accessToken, String username) {
		this.accessToken = accessToken;
		this.username = username;
	}

	private String accessToken;
	private String username;

	
	/**
	 * @return the accessToken
	 */
	public String getAccessToken() {
		return accessToken;
	}

	/**
	 * @param accessToken the accessToken to set
	 */
	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	/**
	 * @return the username
	 */
	public String getUsername() {
		return username;
	}

	/**
	 * @param username the username to set
	 */
	public void setUsername(String username) {
		this.username = username;
	}

	
	
}
