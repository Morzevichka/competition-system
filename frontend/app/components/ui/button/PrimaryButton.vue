<template>
    <button type="submit" class="px-4 py-3 rounded-lg
        bg-primary-container text-on-primary font-medium
        hover:bg-primary-hover-container hover:text-on-primary transition-colors
        disabled:opacity-60 disabled:cursor-not-allowed
        flex items-center justify-center gap-2"
    >
        <slot />
    </button>
</template>