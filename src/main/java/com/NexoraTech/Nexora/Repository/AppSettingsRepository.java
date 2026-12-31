package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.AppSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppSettingsRepository extends JpaRepository<AppSettings, Long> {
}
