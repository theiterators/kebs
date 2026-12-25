import {themes as prismThemes} from 'prism-react-renderer';
import type {Config} from '@docusaurus/types';
import type * as Preset from '@docusaurus/preset-classic';


const projectTitle = 'Kebs';
const organizationName = 'theiterators';
const editDocsUrl = 'https://github.com/theiterators/kebs/tree/master/docs/';
// mdoc's output (`sbt docs/mdoc`): docs/ itself holds the hidden checks and an unresolved @VERSION@
const docsPath = '../kebs-docs/target/mdoc';
const navbarTitle = 'kebs';
const projectGitHubUrl = 'https://github.com/theiterators/kebs';

// This runs in Node.js - Don't use client-side code here (browser APIs, JSX...)

const config: Config = {
  title: 'Kebs',
  tagline: 'Scala library for eliminating boilerplate.',
  favicon: 'https://raw.githubusercontent.com/theiterators/kebs/master/logo.png',

  // Future flags, see https://docusaurus.io/docs/api/docusaurus-config#future
  future: {
    v4: true, // Improve compatibility with the upcoming Docusaurus v4
  },

  // Set the production url of your site here
  url: 'https://www.iteratorshq.com',
  // Set the /<baseUrl>/ pathname under which your site is served
  // For GitHub pages deployment, it is often '/<projectName>/'
  baseUrl: '/open-source/kebs/',
  trailingSlash: true,

  // GitHub pages deployment config.
  // If you aren't using GitHub pages, you don't need these.
  organizationName: 'theiterators', // Usually your GitHub org/user name.
  projectName: 'kebs', // Usually your repo name.

  // Built for www.iteratorshq.com/open-source/kebs/ and hosted on GitHub Pages, which iteratorshq.com
  // reads from. The github.io address sends visitors to the same page there.
  headTags: [
    {
      tagName: 'script',
      attributes: {},
      innerHTML:
        "if (location.hostname.endsWith('github.io')) { location.replace('https://www.iteratorshq.com/open-source' + location.pathname + location.search + location.hash); }",
    },
  ],

  onBrokenLinks: 'throw',
  markdown: {
    hooks: {
      onBrokenMarkdownLinks: 'warn',
    },
  },

  // Even if you don't use internationalization, you can use this field to set
  // useful metadata like html lang. For example, if your site is Chinese, you
  // may want to replace "en" with "zh-Hans".
  i18n: {
    defaultLocale: 'en',
    locales: ['en'],
  },

  presets: [
    [
      'classic',
      {
        docs: {
          sidebarPath: './sidebars.ts',
          editUrl: ({docPath}) => editDocsUrl + docPath,
          path: docsPath
        },
        blog: false,
        theme: {
          customCss: './src/css/custom.css',
        },
      } satisfies Preset.Options,
    ],
  ],

  themeConfig: {
    // Replace with your project's social card
    image: 'img/social-card.png',
    metadata: [
      {property: 'og:type', content: 'website'},
      {property: 'og:site_name', content: 'Kebs'},
      {property: 'og:image:width', content: '1280'},
      {property: 'og:image:height', content: '640'},
      {property: 'og:image:alt', content: 'Kebs by Iterators. No hand-written codecs or mappings for your own types.'},
      {name: 'twitter:image:alt', content: 'Kebs by Iterators. No hand-written codecs or mappings for your own types.'},
      {name: 'twitter:site', content: '@iteratorshq'},
    ],
    navbar: {
      title: 'Kebs',
      logo: {
        alt: 'Kebs',
        src: 'https://raw.githubusercontent.com/theiterators/kebs/master/logo.png',
      },
      items: [
        {
          type: 'docSidebar',
          sidebarId: 'tutorialSidebar',
          position: 'left',
          label: 'Documentation',
        },
        {
          href: 'https://www.iteratorshq.com/open-source/',
          label: 'Iterators open source',
          position: 'right',
        },
        {
          href: 'https://github.com/theiterators/kebs',
          label: 'GitHub',
          position: 'right',
        },
      ],
    },
    footer: {
      style: 'dark',
      links: [
        {
          title: 'Docs',
          items: [
            {
              label: 'Introduction',
              to: '/docs/intro',
            },
          ],
        },
        {
          title: 'Community',
          items: [
            {
              label: 'Twitter',
              href: 'https://twitter.com/iteratorshq',
            },
            {
              label: 'GitHub',
              href: projectGitHubUrl,
            }
          ],
        },
        {
          title: 'More',
          items: [
            {
              label: 'GitHub',
              href: 'https://github.com/theiterators/kebs',
            },
            {
              label: 'Iterators open source',
              href: 'https://www.iteratorshq.com/open-source/',
            },
            {
              label: 'Work with Iterators',
              href: 'https://www.iteratorshq.com/contact/',
            },
          ],
        },
      ],
      copyright: `Copyright © ${new Date().getFullYear()} <a href="https://www.iteratorshq.com">Iterators</a> sp. z o.o.`,
    },
    prism: {
      theme: prismThemes.github,
      darkTheme: prismThemes.dracula,
      additionalLanguages: ['java', 'scala'],
    },
  } satisfies Preset.ThemeConfig,
};

export default config;
