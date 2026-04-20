package com.example.movie.mapper;

import com.example.movie.entity.SysConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SysConfigMapper {
    @Select("SELECT * FROM sys_config WHERE config_key = #{key}")
    SysConfig findByKey(String key);

    @Select("SELECT * FROM sys_config")
    List<SysConfig> findAll();

    @Update("UPDATE sys_config SET config_value = #{configValue} WHERE config_key = #{configKey}")
    int updateValue(String configKey, String configValue);
}
