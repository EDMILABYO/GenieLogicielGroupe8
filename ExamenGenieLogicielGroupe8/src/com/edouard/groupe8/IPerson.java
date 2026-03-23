package com.edouard.groupe8;


import java.sql.SQLException;
import java.util.List;

public interface IPerson {
	public int save() throws SQLException;
	public int update() throws SQLException;
	public int delete(int id) throws SQLException;
	public List<IPerson> listPersons() throws SQLException;
	public IPerson personGet(int id) throws SQLException;
	public int getLastId() throws SQLException;
}
