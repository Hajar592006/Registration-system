package model;

public class Course {
        private String code;
        private String title;
        private int creditHours;

        public Course(String code, String title, int creditHours) {
            this.code = code;
            this.title = title;
            this.creditHours = creditHours;
        }

    public Course() {

    }

    public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public int getCreditHours() {
            return creditHours;
        }

        public void setCreditHours(int creditHours) {
            this.creditHours = creditHours;
        }

        public String toFileRecord() {
            return code + "|" + title + "|" + creditHours;
        }

        @Override
        public String toString() {
            return code + " - " + title + " (" + creditHours + " Cr)";
        }

    }

