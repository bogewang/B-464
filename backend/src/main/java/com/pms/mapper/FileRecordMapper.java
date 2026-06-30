package com.pms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.entity.FileRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 文件记录Mapper
 */
@Mapper
public interface FileRecordMapper extends BaseMapper<FileRecord> {

    /**
     * 增加下载次数
     */
    int incrementDownloadCount(@Param("id") Long id);
}
