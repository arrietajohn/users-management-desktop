
package com.jcaa.usersmanagement.application.port.out;

import java.util.List;
import java.util.Map;

public interface CeaQueryPort {

    List<Map<String, Object>> findPersonsBySexAndAgeRange(
            String sex,
            int minimumAge,
            int maximumAge
    ) throws Exception;

    List<Map<String, Object>> findPersonsWithBirthplace()
            throws Exception;

    List<Map<String, Object>> countPersonsByMunicipality()
            throws Exception;

    List<Map<String, Object>> findFamilyRelationships()
            throws Exception;

    List<Map<String, Object>> findAddressHistoryByPersonId(
            int personId
    ) throws Exception;
}
