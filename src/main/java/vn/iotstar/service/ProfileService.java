package vn.iotstar.service;

import vn.iotstar.dto.ProfileForm;

public interface ProfileService {
	ProfileForm findForm(Long userId);
	void update(Long userId, ProfileForm form);
}
