package pt.psoft.g1.psoftg1.bookmanagement.repositories;

import pt.psoft.g1.psoftg1.bookmanagement.model.Book;

public interface BookDataModelMapper {
    BookDataModel toDataModel(Book book);
    Book toDomain(BookDataModel dataModel);
}