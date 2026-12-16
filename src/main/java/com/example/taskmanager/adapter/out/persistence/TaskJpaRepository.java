package com.example.taskmanager.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface TaskJpaRepository extends JpaRepository<TaskJpaEntity, Long> {}
