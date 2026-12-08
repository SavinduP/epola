/**
 * Simple flat produce pictures (G3: real icons instead of coloured dots, faster
 * to recognise and helpful for sellers who read less). Keys match the `icon`
 * field of GET /api/produce. Drawn on a 48×48 grid.
 */
const ART = {
    tomato: {
        tint: '#FDE4E1',
        body: (
            <>
                <circle cx="24" cy="27" r="13" fill="#D93A2B" />
                <ellipse cx="19" cy="23" rx="3" ry="2" fill="#F07A6E" />
                <path d="M24 14l2.5 4.5 5-1.5-3 4 4 2.5-5 .5-1 4-2.5-3.5-2.5 3.5-1-4-5-.5 4-2.5-3-4 5 1.5z" fill="#3E9B4F" />
            </>
        ),
    },
    carrot: {
        tint: '#FFE9D2',
        body: (
            <>
                <path d="M30 17L13 37c-1.5 1.8.5 3.8 2.3 2.3L35 22z" fill="#E8761C" />
                <path d="M20 29l3 2M24 25l3 2M17 33l2.5 1.5" stroke="#B85510" strokeWidth="1.5" strokeLinecap="round" />
                <path d="M31 18c0-5 2-8 5-9-1 3-1 5 0 7 2-2 4-3 7-2-3 1-5 3-6 5 3 0 5 1 6 3-4-1-7-1-9 0z" fill="#3E9B4F" />
            </>
        ),
    },
    beans: {
        tint: '#E4F1E6',
        body: (
            <>
                <path d="M12 34c6-1 12-6 16-14s5-10 9-11c1 4-1 9-5 15s-11 13-19 13c-2 0-3-2-1-3z" fill="#3E9B4F" />
                <path d="M16 36c5-2 10-7 13-12M20 21c-3 5-6 9-10 11" stroke="#2C7A3A" strokeWidth="1.5" strokeLinecap="round" fill="none" />
                <path d="M10 30c3-4 7-9 9-14 1-2 3-3 4-2-1 5-5 11-10 16-1 1-4 1-3 0z" fill="#5FB36D" />
            </>
        ),
    },
    pumpkin: {
        tint: '#FDF3D0',
        body: (
            <>
                <ellipse cx="24" cy="28" rx="15" ry="11" fill="#E89A1C" />
                <path d="M24 17v22M17 18c-3 4-3 16 0 20M31 18c3 4 3 16 0 20" stroke="#C47A0E" strokeWidth="1.5" fill="none" />
                <path d="M23 18c0-4 1-6 4-7l1 2c-2 1-3 3-3 5z" fill="#3E7A2F" />
            </>
        ),
    },
    cabbage: {
        tint: '#E4F1E6',
        body: (
            <>
                <circle cx="24" cy="26" r="14" fill="#8CC97A" />
                <path d="M24 13c-5 4-7 9-7 13M24 13c5 4 7 9 7 13M12 24c5-1 9 1 12 4 3-3 7-5 12-4" stroke="#4E9A44" strokeWidth="1.8" fill="none" strokeLinecap="round" />
                <circle cx="24" cy="28" r="5" fill="#B8E0A6" />
            </>
        ),
    },
    onion: {
        tint: '#F3E6F0',
        body: (
            <>
                <path d="M24 12c3 5 13 9 13 18a13 13 0 0 1-26 0c0-9 10-13 13-18z" fill="#A8547F" />
                <path d="M24 14c-3 6-5 12-4 22M24 14c3 6 5 12 4 22" stroke="#7E3A5E" strokeWidth="1.5" fill="none" />
                <path d="M22 12c0-2 1-4 2-5 1 1 2 3 2 5z" fill="#C9A36B" />
            </>
        ),
    },
    chilli: {
        tint: '#E4F1E6',
        body: (
            <>
                <path d="M30 15c-6 2-9 8-11 14s-5 9-9 10c8 2 15-2 19-9s4-11 1-15z" fill="#2E7D32" />
                <path d="M27 18c-3 3-5 7-6 11" stroke="#5DB262" strokeWidth="1.8" strokeLinecap="round" fill="none" />
                <path d="M30 15c1-3 3-5 6-5" stroke="#6B4F2A" strokeWidth="2.2" strokeLinecap="round" fill="none" />
            </>
        ),
    },
    potato: {
        tint: '#F5EBDD',
        body: (
            <>
                <path d="M11 27c0-8 7-13 15-13s12 5 12 11-6 12-14 12-13-3-13-10z" fill="#C49A62" />
                <circle cx="19" cy="23" r="1.3" fill="#8A6435" />
                <circle cx="28" cy="20" r="1.3" fill="#8A6435" />
                <circle cx="31" cy="29" r="1.3" fill="#8A6435" />
                <circle cx="22" cy="31" r="1.3" fill="#8A6435" />
            </>
        ),
    },
    leeks: {
        tint: '#EEF5E4',
        body: (
            <>
                <rect x="20" y="22" width="8" height="18" rx="4" fill="#F1F3E8" stroke="#C8CFB6" />
                <path d="M21 23c-3-6-6-10-9-12 4 0 8 3 10 7M27 23c2-7 5-11 9-13-1 4-3 9-6 13M24 22c0-6 0-10 1-14 1 4 1 9 1 14" fill="#4E9A44" />
                <path d="M21 40h6" stroke="#B8A27A" strokeWidth="2" strokeLinecap="round" />
            </>
        ),
    },
    brinjal: {
        tint: '#EFE6F5',
        body: (
            <>
                <path d="M27 17c6 2 9 8 7 14-2 7-10 11-17 8-5-2-5-7-2-11 3-4 5-8 6-10 1-1 4-2 6-1z" fill="#6E3B8F" />
                <path d="M20 28c-1 3 0 6 2 7" stroke="#9B6BB8" strokeWidth="1.8" strokeLinecap="round" fill="none" />
                <path d="M22 18c2-3 5-4 8-3l-1 3c2 0 3 1 4 2-3 0-6 0-8-1-1 1-2 1-3-1zM28 15c1-3 3-4 5-4" stroke="#3E7A2F" fill="#3E9B4F" strokeWidth="1.5" strokeLinecap="round" />
            </>
        ),
    },
    okra: {
        tint: '#E4F1E6',
        body: (
            <>
                <path d="M31 13c-3 0-5 3-7 7l-10 17c-1 2 1 3 3 2l14-14c3-3 4-7 3-10z" fill="#5FA86B" />
                <path d="M28 17L15 37M31 17L18 36" stroke="#3E7A44" strokeWidth="1.3" fill="none" />
                <path d="M31 13c1-2 2-3 4-3l-1 4z" fill="#3E7A2F" />
            </>
        ),
    },
    cucumber: {
        tint: '#E4F1E6',
        body: (
            <>
                <rect x="9" y="19" width="30" height="12" rx="6" transform="rotate(-25 24 25)" fill="#3E8E47" />
                <circle cx="18" cy="28" r="1" fill="#B8E0A6" />
                <circle cx="24" cy="24" r="1" fill="#B8E0A6" />
                <circle cx="30" cy="22" r="1" fill="#B8E0A6" />
                <circle cx="22" cy="29" r="1" fill="#B8E0A6" />
            </>
        ),
    },
    banana: {
        tint: '#FDF3D0',
        body: (
            <>
                <path d="M12 20c2 10 10 16 21 14 3-1 5-2 6-4-9 3-18-2-22-11-1-2-5-2-5 1z" fill="#F2C12E" />
                <path d="M15 22c3 7 9 11 17 11" stroke="#C99A0E" strokeWidth="1.5" fill="none" strokeLinecap="round" />
                <path d="M12 20c-1-2 0-4 2-4l1 3z" fill="#6B4F2A" />
            </>
        ),
    },
    papaya: {
        tint: '#FFEADB',
        body: (
            <>
                <ellipse cx="24" cy="25" rx="11" ry="14" fill="#7DB55A" />
                <ellipse cx="24" cy="25" rx="8.5" ry="11.5" fill="#F28C3A" />
                <ellipse cx="24" cy="26" rx="3.5" ry="6" fill="#F9C08A" />
                <circle cx="23" cy="23" r="1.1" fill="#2B2B2B" />
                <circle cx="25" cy="26" r="1.1" fill="#2B2B2B" />
                <circle cx="23" cy="29" r="1.1" fill="#2B2B2B" />
            </>
        ),
    },
    lime: {
        tint: '#EEF7DC',
        body: (
            <>
                <circle cx="24" cy="25" r="13" fill="#6DBB3A" />
                <circle cx="24" cy="25" r="10" fill="#C6E68E" />
                <path d="M24 15v20M14 25h20M17 18l14 14M31 18L17 32" stroke="#8CC955" strokeWidth="1.5" />
                <circle cx="24" cy="25" r="2" fill="#EAF6CF" />
            </>
        ),
    },
};

const FALLBACK = {
    tint: '#E4F1E6',
    body: <circle cx="24" cy="25" r="12" fill="#5FA86B" />,
};

/** Produce picture on its soft round background. Decorative: always show the name next to it. */
export default function ProduceIcon({ icon, size = 56 }) {
    const art = ART[icon] ?? FALLBACK;
    return (
        <svg width={size} height={size} viewBox="0 0 48 48" aria-hidden="true" focusable="false">
            <circle cx="24" cy="24" r="24" fill={art.tint} />
            {art.body}
        </svg>
    );
}

export const PRODUCE_ICON_KEYS = Object.keys(ART);