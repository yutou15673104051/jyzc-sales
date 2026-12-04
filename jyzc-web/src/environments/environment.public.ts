const baseUrl = new URL(window.location.origin + '/services/').href;

export const environment = {
    production: true,
    baseServerUrl: baseUrl,
    qdxc: false,
    public: true
};

