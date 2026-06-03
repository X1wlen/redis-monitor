package com.easy.monitor.mapper;

import com.easy.monitor.entity.Config;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ConfigMapper {

    @Select("SELECT config_value FROM config WHERE config_key = #{configKey}")
    String getValueByKey(String configKey);

    @Select("SELECT * FROM config WHERE config_key = #{configKey}")
    Config findByKey(String configKey);

    @Update("UPDATE config SET config_value = #{value} WHERE config_key = #{key}")
    void updateValueByKey(String key, String value);
}
