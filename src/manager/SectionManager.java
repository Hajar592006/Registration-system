
package manager;

import model.Section;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SectionManager {

    private List<Section> sections;

    public SectionManager() {
        sections = new ArrayList<>();
    }

    public boolean addSection(Section section) {

        if (section == null || section.getSectionId() == null || section.getSectionId().isBlank() || findSectionById(section.getSectionId()) != null) {

            return false;
        }

        sections.add(section);
        return true;
    }

    public boolean updateSection(String id, Section updatedSection) {

        if (id == null || updatedSection == null || updatedSection.getSectionId() == null || updatedSection.getSectionId().isBlank()) {
            return false;
        }

        for (int i = 0; i < sections.size(); i++) {

            if (sections.get(i).getSectionId().equals(id)) {

                Section existingSection = findSectionById(updatedSection.getSectionId());

                if (existingSection != null && !Objects.equals(existingSection.getSectionId(), id)) {
                    return false;
                }

                sections.set(i, updatedSection);
                return true;
            }
        }

        return false;
    }

    public boolean deleteSection(String id) {

        Section section = findSectionById(id);

        if (section == null) {
            return false;
        }

        sections.remove(section);
        return true;
    }

    public Section findSectionById(String id) {

        if (id == null) {
            return null;
        }

        for (Section section : sections) {

            if (section.getSectionId().equals(id)) {
                return section;
            }
        }

        return null;
    }

    public List<Section> getAllSections() {
        return new ArrayList<>(sections);
    }
}
