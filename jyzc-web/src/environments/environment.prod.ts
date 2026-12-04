const baseUrl = new URL(window.location.origin + '/services/').href;

export const environment = {
    production: true,
    baseServerUrl: baseUrl,
    qdxc: false,
    public: false
};

environment.qdxc = environment.baseServerUrl.indexOf("10.213.") > -1;

