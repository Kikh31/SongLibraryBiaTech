package org.parnassolutions.songlibrarybiatech.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class FileExtensionValidator implements ConstraintValidator<FileExtension, MultipartFile> {

    private List<String> allowedExtensions;
    private String constraintTemplate;

    @Override
    public void initialize(FileExtension constraintAnnotation) {
        this.allowedExtensions = List.of(constraintAnnotation.allowedExtensions());
        this.constraintTemplate = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return false;
        }

        boolean isValid = allowedExtensions.stream().anyMatch(originalFilename::endsWith);

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(constraintTemplate + ". Allowed extensions: " + allowedExtensions.toString())
                    .addConstraintViolation();
        }

        return isValid;
    }
}
