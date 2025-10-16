package pt.psoft.g1.psoftg1.bookmanagement.api;


/**
 * Data Transfer Object (DTO) representing an ISBN.
 * <p>
 * This class is used to encapsulate the ISBN value for book-related operations
 * such as creation, update, or retrieval in the book management API.
 * </p>
 */
public class IsbnDTO {
    private String isbn;

    /**
     * Returns the ISBN value.
     *
     * @return the ISBN as a {@code String}
     */
    public String getIsbn() {
        return isbn;
    }

    /**
     * Sets the ISBN value.
     *
     * @param isbn the ISBN to set
     */
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

}
