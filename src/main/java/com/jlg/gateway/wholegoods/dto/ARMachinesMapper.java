package com.jlg.gateway.wholegoods.dto;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class ARMachinesMapper implements RowMapper<ARMachineDTO> {

    @Override
    public ARMachineDTO mapRow(ResultSet rs, int rowNum) throws SQLException 
    {
    	return new ARMachineDTO(rs.getString("machine_name"), rs.getString("machine_type"), rs.getString("image_thumbnail"));
    }
}
