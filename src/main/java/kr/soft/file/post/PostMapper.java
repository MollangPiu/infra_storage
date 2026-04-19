package kr.soft.file.post;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PostMapper {

    int insertPost(PostDto postDto);

    List<PostDto> findAll();

    PostDto findById(Long id);
}