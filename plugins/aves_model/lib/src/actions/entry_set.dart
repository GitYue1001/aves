enum EntrySetAction {
  // general
  changeLayout,
  select,
  selectAll,
  selectNone,
  // browsing
  searchCollection,
  toggleLayoutBar,
  toggleTitleSearch,
  addDynamicAlbum,
  addShortcut,
  setHome,
  emptyBin,
  // browsing or selecting
  map,
  slideshow,
  stats,
  rescan,
  // selecting
  share,
  delete,
  restore,
  copy,
  move,
  rename,
  convert,
  copyToClipboard,
  exportGpx,
  toggleFavourite,
  rotateCCW,
  rotateCW,
  flip,
  editDate,
  editLocation,
  editTitleDescription,
  editRating,
  editTags,
  removeMetadata,
  // fab
  pickCollectionFilters,
  pickMultipleMedia,
}

class EntrySetActions {
  static const general = <EntrySetAction>[
    .changeLayout,
    .select,
    .selectAll,
    .selectNone,
  ];

  // `null` items are converted to dividers
  static const pageBrowsing = <EntrySetAction?>[
    .searchCollection,
    .toggleLayoutBar,
    .toggleTitleSearch,
    null,
    .rescan,
  ];

  // exclude bin related actions
  static const collectionEditorBrowsing = <EntrySetAction>[
    .searchCollection,
    .toggleLayoutBar,
    .toggleTitleSearch,
    // only available as a quick action
    .selectAll,
  ];

  // `null` items are converted to dividers
  static const pageSelection = <EntrySetAction?>[
    .share,
    .delete,
    .toggleFavourite,
    null,
    .rescan,
    // export and editing actions are in their subsections
  ];

  // exclude bin related actions
  static const collectionEditorSelectionRegular = <EntrySetAction>[
    .share,
    .delete,
    .toggleFavourite,
    .selectAll,
    // editing actions are in their subsection
  ];

  static const collectionEditorSelectionEdit = <EntrySetAction>[
  ];

  static const edit = <EntrySetAction>[
  ];

  static const export = <EntrySetAction>[
  ];

  static const fab = <EntrySetAction>[
    .pickCollectionFilters,
    .pickMultipleMedia,
  ];
}
