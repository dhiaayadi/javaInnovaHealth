package entities;

import java.sql.SQLException;
import java.util.List;

public interface CrudInscriptionFormation<InscFor> {
    public void ajouter(InscFor i);
    public void modifier(InscFor i);
    public void supprimer(int id) throws SQLException;
    public List<InscriptionFormation> Show();

}
