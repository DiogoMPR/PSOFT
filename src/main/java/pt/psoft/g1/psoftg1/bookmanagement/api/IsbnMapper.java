package pt.psoft.g1.psoftg1.bookmanagement.api;

import pt.psoft.g1.psoftg1.bookmanagement.model.Isbn;

/**
 * Mapper class for converting between ISBN-related domain objects and DTOs.
 * <p>
 * This class is intended to handle transformations between internal representations
 * of ISBNs and their external representations used in API communication.
 * </p>
 */
 public class IsbnMapper {
    /**
     * Converts an ISBN string to an {@link IsbnDTO}.
     *
     * @param isbn the ISBN string to convert
     * @return an {@link IsbnDTO} containing the given ISBN
     */
    public static IsbnDTO toDto(String isbn) {
        IsbnDTO dto = new IsbnDTO();
        dto.setIsbn(isbn);
        return dto;
    }

    /**
     * Extracts the ISBN string from an {@link IsbnDTO}.
     *
     * @param dto the {@link IsbnDTO} to extract the ISBN from
     * @return the ISBN string
     */
    public static String fromDto(IsbnDTO dto) {
        return dto != null ? dto.getIsbn() : null;
    }


    /**
     * Converts an {@link IsbnDTO} to an {@link Isbn} domain object.
     * <p>
     * This method validates the ISBN format and throws an {@link IllegalArgumentException}
     * if the ISBN is invalid.
     * </p>
     *
     * @param dto the {@link IsbnDTO} to convert
     * @return a valid {@link Isbn} domain object
     * @throws IllegalArgumentException if the ISBN is invalid or DTO is null
     */
    public static Isbn fromDtoToDomain(IsbnDTO dto) {
        if (dto == null || dto.getIsbn() == null) {
            throw new IllegalArgumentException("IsbnDTO or its ISBN value cannot be null.");
        }
        return new Isbn(dto.getIsbn());
    }
}
