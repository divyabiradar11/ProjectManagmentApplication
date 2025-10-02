//package com.zosh.service;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Optional;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.zosh.exception.LabelNotFoundException;
//import com.zosh.model.Label;
//import com.zosh.model.User;
//import com.zosh.repository.LabelRepository;
//
//@Service
//@RequiredArgsConstructor
//public class LabelServiceImpl implements LabelService {
//
//private final  LabelRepository labelRepository;
//    @Override
//    public Label createLabel(Label label, User user) {
//        return null;
//
//
//
//    // Check if label already exists for the project
//    Optional<Label> existingLabelOpt = labelRepository.findByNameAndProjectId(label.getName(), label.getProjectId());
//
//    if(existingLabelOpt.isPresent())
//
//    {
//        Label existingLabel = existingLabelOpt.get();
//        if (existingLabel.isVisible()) {
//            throw new RuntimeException("Label already exists for this project");
//        } else {
//            // If previously deleted, restore it
//            existingLabel.setVisible(true);
//            existingLabel.setAdded(false); // optional: reset added flag
//            return labelRepository.save(existingLabel);
//        }
//    }
//
//
