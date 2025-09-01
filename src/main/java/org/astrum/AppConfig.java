package org.astrum;

public class AppConfig {
    private String workingDirectoryPath;
    private String geo;
    private String offerName;
    private String siteName;
    private String celebName;
    private String mark;
    private int version;
    private boolean isForm;
    private boolean upload;

    public AppConfig() {
        this.workingDirectoryPath = ".";
        this.geo = "BR";
        this.offerName = "Immediate Luminary";
        this.siteName = "Globo";
        this.celebName = "Name";
        this.mark = "";
        this.version = 1;
        this.isForm = false;
        this.upload = false;
    }

    public String getWorkingDirectoryPath() {
        return workingDirectoryPath;
    }

    public void setWorkingDirectoryPath(String path) {
        this.workingDirectoryPath = path;
    }

    public String getGeo() {
        return geo;
    }

    public void setGeo(String geo) {
        this.geo = geo;
    }

    public String getOfferName() {
        return offerName;
    }

    public void setOfferName(String offerName) {
        this.offerName = offerName;
    }

    public String getSiteName() {
        return siteName;
    }

    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    public String getCelebName() {
        return celebName;
    }

    public void setCelebName(String celebName) {
        this.celebName = celebName;
    }

    public String getMark() {
        return mark;
    }

    public void setMark(String mark) {
        this.mark = mark;
    }

    public int getVersion() {
        return version;
    }

    public boolean isUploadMode() {
        return upload;
    }

    public void incrementVersion() {
        int currentVersion = getVersion();
        this.version = currentVersion += 1;
    }

    public boolean isForm() {
        return isForm;
    }

    public void setForm(boolean isForm) {
        this.isForm = isForm;
    }

    public void toggleUploadMode() {
        this.upload = !isUploadMode();
    }

    @Override
    public String toString() {
        return "AppConfig{" +
                "geo='" + geo + '\'' +
                ", offerName='" + offerName + '\'' +
                ", siteName='" + siteName + '\'' +
                ", celebName='" + celebName + '\'' +
                ", isForm=" + isForm +
                ", mark='" + mark + '\'' +
                ", version='" + version + '\'' +
                '}';
    }    
}
