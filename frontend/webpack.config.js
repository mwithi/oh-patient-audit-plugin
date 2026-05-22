const { ModuleFederationPlugin } = require('webpack').container;
const HtmlWebpackPlugin = require('html-webpack-plugin');
const path = require('path');

const isDev = process.env.NODE_ENV !== 'production';

module.exports = {
    entry: isDev ? './src/dev/index.js' : './src/index.js',
    mode: isDev ? 'development' : 'production',

    output: {
        filename: 'bundle.js',
        path: path.resolve(__dirname, 'dist'),
        publicPath: 'auto',
        clean: true,
    },

    resolve: {
        extensions: ['.js', '.jsx'],
    },

    module: {
        rules: [
            {
                test: /\.jsx?$/,
                exclude: /node_modules/,
                use: {
                    loader: 'babel-loader',
                    options: {
                        presets: ['@babel/preset-react'],
                    },
                },
            },
            {
                test: /\.css$/,
                use: ['style-loader', 'css-loader'],
            },
        ],
    },

    plugins: [
        new ModuleFederationPlugin({
            name: 'patientaudit',
            filename: 'remoteEntry.js',
            exposes: {
                // Expose ogni componente che il plugin contribuisce a OH UI.
                // La chiave deve corrispondere a quanto dichiarato in BundleDescriptor.
                './Banner': './src/Banner.jsx',
            },
			shared: {
				react: { singleton: true, requiredVersion: false },
				'react-dom': { singleton: true, requiredVersion: false },
			},
        }),

        // HtmlWebpackPlugin solo in dev — serve la pagina di sviluppo standalone
        ...(isDev ? [
            new HtmlWebpackPlugin({
                template: './public/index.html',
                title: 'Patient Audit Plugin — Dev',
            }),
        ] : []),
    ],

    devServer: {
        port: 3001,
        hot: true,
        headers: {
            // CORS obbligatorio: OH UI (porta diversa) deve poter caricare il bundle
            'Access-Control-Allow-Origin': '*',
            'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, PATCH, OPTIONS',
            'Access-Control-Allow-Headers': 'X-Requested-With, content-type, Authorization',
        },
        // Permette di vedere gli errori di compilazione in overlay nel browser
        client: {
            overlay: true,
        },
    },

    // Source maps in dev per debug comodo
    devtool: isDev ? 'eval-source-map' : false,
};
