package com.jlg.gateway.wholegoods.mapper;

import com.jlg.gateway.wholegoods.dto.picklist.PickListDbResponseDTO;
import com.jlg.gateway.wholegoods.vo.PickListDbResponseVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PicklistDbResponseMapper implements Mapper<PickListDbResponseDTO, PickListDbResponseVO>{

    private static final Logger LOG = LoggerFactory.getLogger(PicklistDbResponseMapper.class);

    @Autowired
    private Map<String, String> metaData;

    @Override
    public PickListDbResponseVO map(PickListDbResponseDTO input) {
        List<Map<String, String>> responsePropertyMapList = new ArrayList<>();
        Map<String, String> responsePropertyMap = new HashMap<>();

        if(input != null && input.getResultSet() != null && !input.getResultSet().isEmpty()){
            for(Map<String, String> propertyMap : input.getResultSet()) {
                responsePropertyMap = new HashMap<>();
                for (Map.Entry<String, String> mapEntry : propertyMap.entrySet()) {
                    String key = mapEntry.getKey().toLowerCase();
                    String value = mapEntry.getValue();
                    String propertyName = metaData.get(key);
                    if (propertyName != null) {
                        responsePropertyMap.put(propertyName, value);
                    }else{
                        LOG.warn("Parts Metadata do not have value for key : {} ", key);
                    }
                }
                if(!responsePropertyMap.isEmpty()) {
                    responsePropertyMapList.add(responsePropertyMap);
                }

            }
        }
        PickListDbResponseVO response = new PickListDbResponseVO();
        response.setParts(responsePropertyMapList);
        return response;
    }


}
