package vn.iotstar.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import vn.iotstar.dto.CategoryDTO;
import vn.iotstar.entity.Category;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {
	CategoryDTO toDto(Category category);

	@Mapping(target = "createdAt", ignore = true)
	Category toEntity(CategoryDTO dto);
}
