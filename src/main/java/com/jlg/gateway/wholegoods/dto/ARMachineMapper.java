package com.jlg.gateway.wholegoods.dto;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class ARMachineMapper implements RowMapper<ARMachineDTO> {

    @Override
    public ARMachineDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
    	ARMachineDTO machine = new ARMachineDTO();
    	machine.setAmericasTitle(rs.getString("americas_title"));
    	machine.setConfiguration(rs.getString("configuration"));
    	machine.setDecals(rs.getString("decals"));
    	machine.setHandling(rs.getString("handling"));
    	machine.setImageThumbnail(rs.getString("image_thumbnail"));
    	machine.setInspections(rs.getString("inspections"));
    	machine.setMachineName(rs.getString("machine_name"));
    	machine.setMachineType(rs.getString("machine_type"));
    	machine.setMachineViz(rs.getString("machine_viz"));
    	machine.setMachineVizFlow(rs.getString("machine_viz_flow"));
    	machine.setOperationalLocation(rs.getString("operational_location"));
    	machine.setSpecifications(rs.getString("specifications"));
    	machine.setWorkingCapacity(rs.getString("working_capacity"));
    	machine.setWorkingCapacityCategory(rs.getString("working_capacity_category"));
    	machine.setWorldTitle(rs.getString("world_title"));
    	return machine;
    }

}
