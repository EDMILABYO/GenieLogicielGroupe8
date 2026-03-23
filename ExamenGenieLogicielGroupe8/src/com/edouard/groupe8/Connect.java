package com.edouard.groupe8;

public class Connect {
	private String server;
	private String data;
	private String user;
	private String password;
	private int port;
	private int db;
	
	public Connect() {
	}

	public Connect(String server, String data, String user, String password, int port, int db) {
		this.server = server;
		this.data = data;
		this.user = user;
		this.password = password;
		this.port = port;
		this.db = db;
	}

	public String getServer() {
		return server;
	}

	public void setServer(String server) {
		this.server = server;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public int getPort() {
		return port;
	}

	public void setPort(int port) {
		this.port = port;
	}
	
	public int getDb() {
		return db;
	}

	public void setDb(int db) {
		this.db = db;
	}

	@Override
	public String toString() {
		StringBuilder strConnect = new StringBuilder();
		switch(this.db) {
		case 1: 
			strConnect.append("jdbc:mysql")
			.append("://")
			.append(this.server)
			.append(":")
			.append(this.port)
			.append("/")
			.append(this.data)
			.append("?user=")
			.append(this.user)
			.append("&password=")
			.append(this.password)
			.append("&serverTimezone=UTC");
			break;
		case 2:
			break;
		case 3: 
			break;
			default:
				throw new IllegalArgumentException("SGBD Inexistant");
		}
		return strConnect.toString();
	}
}